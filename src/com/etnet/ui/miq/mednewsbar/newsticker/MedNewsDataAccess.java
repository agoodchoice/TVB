package com.etnet.ui.miq.mednewsbar.newsticker;

import java.util.LinkedList;
import java.util.List;

import javax.swing.ComboBoxModel;
import javax.swing.SwingUtilities;

import com.etnet.newsscreen.NewsScreen;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.storage.struct.newsstruct.NewsInfoList;

/**
 * @classname : MedNewsDataAccess.java
 * @author : chris
 * @version :
 * @data : 2011-4-7
 */
public class MedNewsDataAccess {

    private MedDataList medInfoList = new MedDataList(10);
    ComboBoxModel model;

    public MedNewsDataAccess(MedNewsModel model) {
        this.model = model;
        model.setInfoList(medInfoList.getInfoList());
    }

    public boolean update(DataStruct obj) {
        boolean needUpdate = false;
        NewsInfoList list = (NewsInfoList) obj;
        
        if (list.size() > 0) {
            needUpdate = medInfoList.add(list);
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                ((MedNewsModel) model).setInfoList(medInfoList.getInfoList());
            }
        });
        
        // System.out.println("list : " + list.get(0).getNewsID() + ", headline : " + list.get(0).getNewsHeadLine());
        return needUpdate;
    }

    public void clearData() {
        medInfoList.clear();
        ((MedNewsModel) model).setInfoList(medInfoList.getInfoList());
    }

    class MedDataList {
        private List<NewsInfo> infoList = new LinkedList<NewsInfo>();
        private int limitSize = -1;

        public MedDataList(int limitSize) {
            this.limitSize = limitSize;
        }
        
        public boolean checkNewsDelete(NewsInfoList newsInfoList_to_add) {
            boolean needUpdate = false;
            List<NewsInfo> list_to_add = newsInfoList_to_add.getList();
            int size = list_to_add.size();
        	
        	for(int i=0; i < size ; i++ ) {
        		NewsInfo info = list_to_add.get(i);
        		if(info!= null &&( info.isRestricted() || info.getNewsState() == NewsStorage.NEWS_STATE_REMOVE)) {

        			newsInfoList_to_add.remove(i);
        			size--;
					i--;
					
                    int infoList_Existing_size = this.infoList.size();
                    for(int j = 0; j < infoList_Existing_size ; j++ ) {
                    	NewsInfo newsInfo = this.infoList.get(j);
        				if(info.getNewsID() != null &&  newsInfo.getNewsID() != null && info.getNewsID().equals(newsInfo.getNewsID()) ) {
        					this.infoList.remove(j);
        					//infoList_Existing_size--;
        					//j--;
        					needUpdate = true;
        					break;
        				}
                    }
        		}
        	}

            return needUpdate;
        }
        
        public boolean add(NewsInfoList newsInfoList) {
            boolean needUpdate = false;
            needUpdate = checkNewsDelete(newsInfoList);
            
            List<NewsInfo> list = newsInfoList.getList();
            int currentNewsSize = this.infoList.size();

            if (list.size() == 1) {
                NewsInfo updateInfo = list.get(0);
                switch (updateInfo.getNewsState()) {
                case NewsStorage.NEWS_STATE_ADD:
                    int indexA = NewsScreen.findInsertedNewsTableRowIndex(infoList, updateInfo);
                    if (indexA < limitSize && indexA > -1) {
                        infoList.add(indexA, updateInfo);
                        if (infoList.size() > limitSize) {
                            infoList.remove(limitSize);
                        }
                        needUpdate = true;
                    }
                    break;
                case NewsStorage.NEWS_STATE_UPDATE:
                    int indexU = NewsScreen.findNewsTableRowIndex(infoList, updateInfo);
                    if (indexU < limitSize && indexU > -1) {
                        infoList.set(indexU, updateInfo);
                        needUpdate = true;
                    }
                    break;
                    
                default:
                    break;
                }
            } else {
            	
            	int loopSize  = (limitSize - currentNewsSize);
            	if(loopSize > list.size()){
            		loopSize =list.size();
            	}
            	
                for (int i = 0; i < loopSize; i++) {
                	NewsInfo info  = list.get(i);
                	if(info != null && !info.isRestricted() && info.getNewsState() != NewsStorage.NEWS_STATE_REMOVE )
                    ((LinkedList<NewsInfo>) infoList).add(i, list.get(i));
                }

                needUpdate = true;
            }
            return needUpdate;

        }

        public List<NewsInfo> getInfoList() {
            return infoList;
        }

        public void clear() {
            infoList.clear();
        }
    }
}
